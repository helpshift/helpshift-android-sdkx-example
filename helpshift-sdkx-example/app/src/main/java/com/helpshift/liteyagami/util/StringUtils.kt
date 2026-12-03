package com.helpshift.liteyagami.util

fun isBooleanValue(value: String): Boolean {
    return "true".equals(value, ignoreCase = true) || "false".equals(value, ignoreCase = true)
}

fun generatePrettyStringForMap(map: Map<String, Any>, indentSpace: String): String {
    val sb = StringBuilder()
    sb.append("{ \n")

    map.forEach({ entry ->
        sb.append(indentSpace)
        sb.append("\"${entry.key}\" : ")

        when(val value = entry.value) {
            is String -> {
                sb.append("\"$value\"")
            }
            is Array<*> -> {
                sb.append("[");
                value.forEach {
                    sb.append(it).append(", ");
                }
                sb.delete(sb.length - 2, sb.length);
                sb.append("]");
            }
            is Map<*, *> -> {
                sb.append(generatePrettyStringForMap(value as Map<String, Any>, "$indentSpace  "))
            }
            else -> {
                sb.append(value)
            }
        }
        sb.append("\n").append(indentSpace)
    })
    sb.append("}")
    return sb.toString()
}