package st.evening.mc.overture.attributes.util

import st.evening.mc.prelude.api.util.math.Arithmetic

enum class Compounder {
    ADDITIVE {
        override fun <T> compound(arith: Arithmetic<T>, x: T, y: T): T = arith.run { x + y - one }
    },
    MULTIPLICATIVE {
        override fun <T> compound(arith: Arithmetic<T>, x: T, y: T): T = arith.run { x * y }
    };

    abstract fun <T> compound(arith: Arithmetic<T>, x: T, y: T): T
}
