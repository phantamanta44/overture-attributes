package st.evening.mc.overture.attributes.attribute

interface DispositionalAttribute {
    val disposition: AttributeDisposition
}

enum class AttributeDisposition {
    POSITIVE, NEGATIVE, NEUTRAL
}
