package com.portfolio.focusstream
import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
class InboxListener:NotificationListenerService(){
 override fun onNotificationPosted(sbn:StatusBarNotification){
  val store=InboxStore(this)
  if(!store.enabled||sbn.packageName==packageName||sbn.isOngoing)return
  val extras=sbn.notification.extras
  val title=extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.take(150).orEmpty()
  val text=extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.take(300).orEmpty()
  if(title.isBlank()&&text.isBlank())return
  // Keep message details on the device. Sensitive codes are redacted before storage.
  val safe=text.replace(Regex("\\b\\d{4,8}\\b"),"••••")
  store.append(Notice(sbn.key,sbn.packageName,title.replace(Regex("\\b\\d{4,8}\\b"),"••••"),safe,Classifier.category(title,safe),sbn.postTime))
 }
}
