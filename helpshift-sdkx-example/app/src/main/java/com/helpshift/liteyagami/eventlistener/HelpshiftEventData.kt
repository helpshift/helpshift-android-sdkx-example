package com.helpshift.liteyagami.eventlistener

data class HelpshiftEventData(val eventName: String?,
                              val data: Map<String, Any>?,
                              val time: Long)