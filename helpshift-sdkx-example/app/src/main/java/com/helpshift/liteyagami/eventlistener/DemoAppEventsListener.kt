package com.helpshift.liteyagami.eventlistener

import com.helpshift.liteyagami.MainApplication
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch


object DemoAppEventsListener {
    private val _tokenFlow = MutableSharedFlow<String>(replay = 1)
    val tokenFlow = _tokenFlow.asSharedFlow()

    fun onPushTokenReceived(token: String) {
        if (token.isBlank()) {
            return
        }
        MainApplication.appCoroutineScope.launch {
            _tokenFlow.emit(token)
        }
    }
}
