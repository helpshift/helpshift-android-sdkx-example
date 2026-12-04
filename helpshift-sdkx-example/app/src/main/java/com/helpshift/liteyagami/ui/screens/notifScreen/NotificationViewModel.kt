package com.helpshift.liteyagami.ui.screens.notifScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.helpshift.liteyagami.InstanceProvider
import com.helpshift.liteyagami.NotificationRepository
import com.helpshift.liteyagami.eventlistener.EventsListener
import com.helpshift.liteyagami.eventlistener.HelpshiftEventData
import com.helpshift.liteyagami.eventlistener.HelpshiftEventsFlow
import com.helpshift.liteyagami.storage.StorageConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class NotificationViewModel: ViewModel() {
    private val _eventsList = MutableStateFlow<List<HelpshiftEventData>>(emptyList())
    val eventList = _eventsList.asStateFlow()

    private val _notificationsList = MutableStateFlow<List<JSONObject?>>(emptyList())
    val notificationsList = _notificationsList.asStateFlow()

    init {
        _eventsList.value = HelpshiftEventsFlow.getHelpshiftEvents()
        viewModelScope.launch {
            EventsListener.eventsFlow.collect() {
                _eventsList.update { current ->
                    current + it
                }
            }
        }

        val notifsStr = InstanceProvider.getInstance().appStorage
            .storageGet(StorageConstants.PUSH_PAYLOAD_KEY)
        val jsonArray = JSONArray(notifsStr.takeIf { it?.isNotEmpty()?: false }?: "[]")

        val notifsList = MutableList(jsonArray.length()) { index ->
            jsonArray.getJSONObject(index)
        }

        _notificationsList.value = notifsList
        viewModelScope.launch {
            NotificationRepository.notificationsFlow.collect() {
                _notificationsList.update { current ->
                    current + it
                }
            }
        }
    }


}