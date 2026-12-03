"""Fails when a method has the name of a method it inherits but a different signature.

That is the shape of the 1.21-to-1.20.1 port bug: `renderBackground(GuiGraphics, int, int, float)` or
`render(GuiGraphics, DeltaTracker)` reads like an override, compiles as a brand new method, and is never called.
javac cannot see it because a missing @Override is not an error, so this walks the compiled classes and their real
supertype closure instead of pattern-matching source text.

Usage:
    python check_hook_overrides.py --classes build/classes/java/main \
        --classes build/classes/java/debug --classpath-file build/tmp/hook-classpath.txt
Repeat --classes for every output directory: they are scanned as one tree, so a call from any of them counts as a
caller and a supertype can live in another one.
Exit status is 1 when a suspect method is found, so a Gradle task can fail the build on it.
"""

import argparse
import os
import struct
import sys
import zipfile

ACC_PRIVATE = 0x0002
ACC_STATIC = 0x0008
ACC_SYNTHETIC = 0x1000
ACC_BRIDGE = 0x0040

PRIMITIVES = {
    "I": "int",
    "J": "long",
    "Z": "boolean",
    "F": "float",
    "D": "double",
    "B": "byte",
    "C": "char",
    "S": "short",
    "V": "void",
}


def _skip_constant_pool(data):
    """Returns the offset just past the constant pool."""
    pos = 10
    count = struct.unpack_from(">H", data, 8)[0]
    index = 1
    while index < count:
        tag = data[pos]
        pos += 1
        if tag == 1:
            pos += 2 + struct.unpack_from(">H", data, pos)[0]
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            pos += 4
        elif tag in (5, 6):
            pos += 8
            index += 1
        elif tag in (7, 8, 16, 19, 20):
            pos += 2
        elif tag == 15:
            pos += 3
        else:
            raise ValueError(f"unknown constant pool tag {tag}")
        index += 1
    return pos


def _constant_pool(data):
    """Returns the UTF-8, Class, NameAndType and method-reference entries the check needs."""
    pos = 10
    count = struct.unpack_from(">H", data, 8)[0]
    utf8 = {}
    class_names = {}
    name_and_types = {}
    method_refs = []
    index = 1
    while index < count:
        tag = data[pos]
        pos += 1
        if tag == 1:
            length = struct.unpack_from(">H", data, pos)[0]
            pos += 2
            utf8[index] = data[pos : pos + length].decode("utf-8", "replace")
            pos += length
        elif tag == 12:
            name_and_types[index] = struct.unpack_from(">HH", data, pos)
            pos += 4
        elif tag in (10, 11):
            method_refs.append(struct.unpack_from(">HH", data, pos))
            pos += 4
        elif tag in (3, 4, 9, 17, 18):
            pos += 4
        elif tag in (5, 6):
            pos += 8
            index += 1
        elif tag in (7, 8, 16, 19, 20):
            if tag == 7:
                class_names[index] = struct.unpack_from(">H", data, pos)[0]
            pos += 2
        elif tag == 15:
            pos += 3
        else:
            raise ValueError(f"unknown constant pool tag {tag}")
        index += 1
    refs = set()
    for _, name_and_type in method_refs:
        if name_and_type in name_and_types:
            name_index, descriptor_index = name_and_types[name_and_type]
            refs.add((utf8.get(name_index), utf8.get(descriptor_index)))
    return utf8, class_names, refs


def _members(data, pos):
    """Reads a members table (fields or methods) and returns (offset past it, list of (access, name, descriptor, attrs))."""
    count = struct.unpack_from(">H", data, pos)[0]
    pos += 2
    members = []
    for _ in range(count):
        access, name_index, descriptor_index = struct.unpack_from(">HHH", data, pos)
        pos += 6
        attribute_count = struct.unpack_from(">H", data, pos)[0]
        pos += 2
        attributes = []
        for _ in range(attribute_count):
            attribute_name, length = struct.unpack_from(">HI", data, pos)
            pos += 6
            attributes.append((attribute_name, pos, length))
            pos += length
        members.append((access, name_index, descriptor_index, attributes))
    return pos, members


def _first_line(data, start, utf8):
    """First line number of a Code attribute, or 0 when the compiler left the table out."""
    pos = start + 4
    pos += 4 + struct.unpack_from(">I", data, pos)[0]
    pos += 2 + struct.unpack_from(">H", data, pos)[0] * 8
    count = struct.unpack_from(">H", data, pos)[0]
    pos += 2
    for _ in range(count):
        attribute_name, length = struct.unpack_from(">HI", data, pos)
        pos += 6
        if utf8.get(attribute_name) == "LineNumberTable" and length >= 4:
            # count, then (start_pc, line) pairs: the line is the second short of the first pair.
            return struct.unpack_from(">H", data, pos + 4)[0]
        pos += length
    return 0


def parse_class(data):
    """Returns super name, interfaces, source file and the declared methods with their first line."""
    if data[:4] != b"\xca\xfe\xba\xbe":
        raise ValueError("not a class file")
    utf8, class_names, refs = _constant_pool(data)
    pos = _skip_constant_pool(data)
    super_index = struct.unpack_from(">H", data, pos + 4)[0]
    pos += 6
    interface_count = struct.unpack_from(">H", data, pos)[0]
    pos += 2
    interfaces = []
    for _ in range(interface_count):
        interfaces.append(utf8[class_names[struct.unpack_from(">H", data, pos)[0]]])
        pos += 2
    pos, _ = _members(data, pos)
    pos, methods = _members(data, pos)

    declared = []
    bridges = set()
    for access, name_index, descriptor_index, attributes in methods:
        if access & ACC_BRIDGE:
            # A bridge method is the compiler's proof that some declaration in this class does override, usually with a
            # narrowed parameter or return type (covariant override, generic erasure). Those are not mismatches.
            bridges.add(utf8[name_index])
            continue
        if access & ACC_SYNTHETIC:
            continue
        line = 0
        for attribute_name, start, _ in attributes:
            if utf8.get(attribute_name) == "Code":
                line = _first_line(data, start, utf8)
                break
        declared.append((access, utf8[name_index], utf8[descriptor_index], line))

    source = None
    attribute_count = struct.unpack_from(">H", data, pos)[0]
    pos += 2
    for _ in range(attribute_count):
        attribute_name, length = struct.unpack_from(">HI", data, pos)
        pos += 6
        if utf8.get(attribute_name) == "SourceFile":
            source = utf8[struct.unpack_from(">H", data, pos)[0]]
        pos += length
    return {
        "super": utf8[class_names[super_index]] if super_index else None,
        "interfaces": interfaces,
        "source": source,
        "methods": declared,
        "bridges": bridges,
        "refs": refs,
    }


def pretty(descriptor):
    """Turns a method descriptor into something a reader can compare against a Java signature."""
    args = descriptor[descriptor.index("(") + 1 : descriptor.index(")")]
    names = []
    index = 0
    while index < len(args):
        array = ""
        while args[index] == "[":
            array += "[]"
            index += 1
        if args[index] == "L":
            end = args.index(";", index)
            names.append(args[index + 1 : end].rsplit("/", 1)[-1] + array)
            index = end + 1
        else:
            names.append(PRIMITIVES.get(args[index], args[index]) + array)
            index += 1
    return ", ".join(names)


class Index:
    """Lazily reads class bytes from our output directory and from the compile classpath."""

    def __init__(self, classes_dirs, classpath):
        self.classes_dirs = classes_dirs
        self.entries = [entry for entry in classpath if entry]
        self.cache = {}
        self.jars = {}

    def _bytes(self, internal_name):
        relative = os.path.join(*internal_name.split("/")) + ".class"
        for classes_dir in self.classes_dirs:
            candidate = os.path.join(classes_dir, relative)
            if os.path.isfile(candidate):
                with open(candidate, "rb") as handle:
                    return handle.read()
        for entry in self.entries:
            if os.path.isdir(entry):
                candidate = os.path.join(entry, relative)
                if os.path.isfile(candidate):
                    with open(candidate, "rb") as handle:
                        return handle.read()
                continue
            jar = self.jars.get(entry, "unset")
            if jar == "unset":
                try:
                    jar = zipfile.ZipFile(entry)
                except (OSError, zipfile.BadZipFile):
                    jar = None
                self.jars[entry] = jar
            if jar is None:
                continue
            try:
                handle = jar.open(internal_name + ".class")
            except KeyError:
                continue
            with handle:
                return handle.read()
        return None

    def get(self, internal_name):
        if internal_name not in self.cache:
            data = self._bytes(internal_name)
            self.cache[internal_name] = parse_class(data) if data else None
        return self.cache[internal_name]


def inherited(index, internal_name):
    """Maps every method name in the supertype closure to the owners and signatures that declare it."""
    names = {}
    seen = {internal_name}
    root = index.get(internal_name)
    if root is None:
        return names
    pending = [name for name in [root["super"], *root["interfaces"]] if name]
    while pending:
        current = pending.pop()
        if current in seen:
            continue
        seen.add(current)
        ancestor = index.get(current)
        if ancestor is None:
            continue
        for access, name, descriptor, _ in ancestor["methods"]:
            # Static and private methods are not inherited, so a same-name method cannot be an override of them.
            if access & (ACC_STATIC | ACC_PRIVATE):
                continue
            names.setdefault(name, []).append((current.replace("/", "."), descriptor))
        pending.extend(name for name in [ancestor["super"], *ancestor["interfaces"]] if name)
    return names


def scan(index, classes_dirs):
    findings = []
    called = set()
    for classes_dir in classes_dirs:
        for root, _, files in os.walk(classes_dir):
            for file_name in files:
                if not file_name.endswith(".class"):
                    continue
                path = os.path.join(root, file_name)
                internal = os.path.relpath(path, classes_dir)[:-6].replace(os.sep, "/")
                info = index.get(internal)
                if info is not None:
                    called |= info["refs"]
    for classes_dir in classes_dirs:
        for root, _, files in os.walk(classes_dir):
            for file_name in sorted(files):
                if not file_name.endswith(".class"):
                    continue
                path = os.path.join(root, file_name)
                internal = os.path.relpath(path, classes_dir)[:-6].replace(os.sep, "/")
                info = index.get(internal)
                if info is None:
                    continue
                names = inherited(index, internal)
                for access, name, descriptor, line in info["methods"]:
                    if access & (ACC_STATIC | ACC_PRIVATE):
                        continue
                    if name in ("<init>", "<clinit>") or name not in names or name in info["bridges"]:
                        continue
                    owners = names[name]
                    if any(other == descriptor for _, other in owners):
                        continue
                    # A helper that happens to reuse the name is fine as long as the mod actually calls it; the bug
                    # this guards against is a method that looks like a hook, overrides nothing, and has no caller.
                    if (name, descriptor) in called:
                        continue
                    nearest = min(owners, key=lambda owner: abs(len(owner[1]) - len(descriptor)))
                    findings.append(
                        (
                            info["source"] or file_name,
                            line,
                            f"{internal.replace('/', '.')}.{name}({pretty(descriptor)})",
                            f"{nearest[0]}.{name}({pretty(nearest[1])})",
                        )
                    )
    return findings


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument(
        "--classes",
        required=True,
        action="append",
        help="class output directory; repeat the flag to scan several as one tree",
    )
    parser.add_argument("--classpath-file", required=True)
    parser.add_argument("--report")
    args = parser.parse_args()

    with open(args.classpath_file, encoding="utf-8") as handle:
        classpath = [line.strip() for line in handle if line.strip()]
    classes_dirs = [os.path.abspath(directory) for directory in args.classes]
    findings = scan(Index(classes_dirs, classpath), classes_dirs)

    if findings:
        text = (
            f"{len(findings)} instance method(s) reuse an inherited method name without declaring that signature and\n"
            "have no caller. A 1.21 signature compiles as a new method and is never called: match the inherited\n"
            "signature, or rename the method if it is not meant to be a hook.\n\n"
            + "\n".join(f"{source}:{line}: {method} -> inherited {nearest}" for source, line, method, nearest in findings)
        )
        status = 1
    else:
        text = "hook overrides: every method that reuses an inherited name also declares its signature"
        status = 0
    if args.report:
        with open(args.report, "w", encoding="utf-8") as handle:
            handle.write(text + "\n")
    print(text)
    return status


if __name__ == "__main__":
    sys.exit(main())
