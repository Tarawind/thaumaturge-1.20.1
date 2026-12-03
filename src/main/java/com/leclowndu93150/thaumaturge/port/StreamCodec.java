package com.leclowndu93150.thaumaturge.port;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * 1.21 replacement for {@code net.minecraft.network.codec.StreamCodec}, reimplemented for 1.20.1.
 */
public interface StreamCodec<B, V> extends StreamDecoder<B, V>, StreamEncoder<B, V> {

    static <B, V> StreamCodec<B, V> of(final StreamEncoder<B, V> encoder, final StreamDecoder<B, V> decoder) {
        return new StreamCodec<B, V>() {
            @Override
            public V decode(B buf) {
                return decoder.decode(buf);
            }

            @Override
            public void encode(B buf, V value) {
                encoder.encode(buf, value);
            }
        };
    }

    static <B, V> StreamCodec<B, V> ofMember(final StreamMemberEncoder<B, V> encoder, final StreamDecoder<B, V> decoder) {
        return new StreamCodec<B, V>() {
            @Override
            public V decode(B buf) {
                return decoder.decode(buf);
            }

            @Override
            public void encode(B buf, V value) {
                encoder.encode(value, buf);
            }
        };
    }

    static <B, V> StreamCodec<B, V> unit(final V value) {
        return new StreamCodec<B, V>() {
            @Override
            public V decode(B buf) {
                return value;
            }

            @Override
            public void encode(B buf, V ignored) {
            }
        };
    }

    default <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> operation) {
        return operation.apply(this);
    }

    default <O> StreamCodec<B, O> map(final Function<? super V, ? extends O> to, final Function<? super O, ? extends V> from) {
        return new StreamCodec<B, O>() {
            @Override
            public O decode(B buf) {
                return to.apply(StreamCodec.this.decode(buf));
            }

            @Override
            public void encode(B buf, O value) {
                StreamCodec.this.encode(buf, from.apply(value));
            }
        };
    }

    default <O extends B> StreamCodec<O, V> mapStream(final Function<O, ? extends B> mapper) {
        return new StreamCodec<O, V>() {
            @Override
            public V decode(O buf) {
                return StreamCodec.this.decode(mapper.apply(buf));
            }

            @Override
            public void encode(O buf, V value) {
                StreamCodec.this.encode(mapper.apply(buf), value);
            }
        };
    }

    @SuppressWarnings("unchecked")
    default <S extends B> StreamCodec<S, V> cast() {
        return (StreamCodec<S, V>) this;
    }

    static <B, C, T1> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> c1, final Function<C, T1> g1, final Function<T1, C> ctor) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                return ctor.apply(c1.decode(buf));
            }

            @Override
            public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value));
            }
        };
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> c1, final Function<C, T1> g1,
            final StreamCodec<? super B, T2> c2, final Function<C, T2> g2,
            final BiFunction<T1, T2, C> ctor) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                return ctor.apply(c1.decode(buf), c2.decode(buf));
            }

            @Override
            public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> c1, final Function<C, T1> g1,
            final StreamCodec<? super B, T2> c2, final Function<C, T2> g2,
            final StreamCodec<? super B, T3> c3, final Function<C, T3> g3,
            final Function3<T1, T2, T3, C> ctor) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                return ctor.apply(c1.decode(buf), c2.decode(buf), c3.decode(buf));
            }

            @Override
            public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> c1, final Function<C, T1> g1,
            final StreamCodec<? super B, T2> c2, final Function<C, T2> g2,
            final StreamCodec<? super B, T3> c3, final Function<C, T3> g3,
            final StreamCodec<? super B, T4> c4, final Function<C, T4> g4,
            final Function4<T1, T2, T3, T4, C> ctor) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                return ctor.apply(c1.decode(buf), c2.decode(buf), c3.decode(buf), c4.decode(buf));
            }

            @Override
            public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> c1, final Function<C, T1> g1,
            final StreamCodec<? super B, T2> c2, final Function<C, T2> g2,
            final StreamCodec<? super B, T3> c3, final Function<C, T3> g3,
            final StreamCodec<? super B, T4> c4, final Function<C, T4> g4,
            final StreamCodec<? super B, T5> c5, final Function<C, T5> g5,
            final Function5<T1, T2, T3, T4, T5, C> ctor) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                return ctor.apply(c1.decode(buf), c2.decode(buf), c3.decode(buf), c4.decode(buf), c5.decode(buf));
            }

            @Override
            public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value));
                c5.encode(buf, g5.apply(value));
            }
        };
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(
            final StreamCodec<? super B, T1> c1, final Function<C, T1> g1,
            final StreamCodec<? super B, T2> c2, final Function<C, T2> g2,
            final StreamCodec<? super B, T3> c3, final Function<C, T3> g3,
            final StreamCodec<? super B, T4> c4, final Function<C, T4> g4,
            final StreamCodec<? super B, T5> c5, final Function<C, T5> g5,
            final StreamCodec<? super B, T6> c6, final Function<C, T6> g6,
            final Function6<T1, T2, T3, T4, T5, T6, C> ctor) {
        return new StreamCodec<B, C>() {
            @Override
            public C decode(B buf) {
                return ctor.apply(
                        c1.decode(buf), c2.decode(buf), c3.decode(buf), c4.decode(buf), c5.decode(buf), c6.decode(buf));
            }

            @Override
            public void encode(B buf, C value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value));
                c5.encode(buf, g5.apply(value));
                c6.encode(buf, g6.apply(value));
            }
        };
    }

    interface CodecOperation<B, S, T> {
        StreamCodec<B, T> apply(StreamCodec<B, S> codec);
    }

    interface Function3<A, B1, C1, R> {
        R apply(A a, B1 b, C1 c);
    }

    interface Function4<A, B1, C1, D, R> {
        R apply(A a, B1 b, C1 c, D d);
    }

    interface Function5<A, B1, C1, D, E, R> {
        R apply(A a, B1 b, C1 c, D d, E e);
    }

    interface Function6<A, B1, C1, D, E, F, R> {
        R apply(A a, B1 b, C1 c, D d, E e, F f);
    }
}
