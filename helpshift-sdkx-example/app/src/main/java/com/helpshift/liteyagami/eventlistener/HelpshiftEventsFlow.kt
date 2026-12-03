package com.helpshift.liteyagami.eventlistener

import android.util.Log
import com.helpshift.liteyagami.MainApplication
import kotlinx.coroutines.launch


object HelpshiftEventsFlow {

    private val helpshiftEvents = ArrayList<HelpshiftEventData>()

    fun startCollectingEvents() {
        MainApplication.appCoroutineScope.launch {
            EventsListener.eventsFlow.collect {
                helpshiftEvents.add(it)
            }
        }
    }

    fun getHelpshiftEvents(): List<HelpshiftEventData> = helpshiftEvents
}