package com.xeno.turbonet

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.os.SystemClock
import java.net.InetAddress

data class EngineReport(val network:String,val dns:String,val ping:String,val rx:Long,val tx:Long,val root:Boolean,val tcp:String)
class EngineController(private val context:Context) {
 fun inspect():EngineReport {
  val cm=context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
  val caps=cm.getNetworkCapabilities(cm.activeNetwork)
  val net=when { caps==null -> "Offline"; caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)->"Wi-Fi"; caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)->"Mobile data"; caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)->"Ethernet"; else->"Other" }
  val t=SystemClock.elapsedRealtime(); val dns=try { InetAddress.getByName("one.one.one.one"); (SystemClock.elapsedRealtime()-t).toString()+" ms" } catch(e:Exception){"Failed"}
  val p=SystemClock.elapsedRealtime(); val ping=try { InetAddress.getByName("1.1.1.1").isReachable(1000); (SystemClock.elapsedRealtime()-p).toString()+" ms probe" } catch(e:Exception){"Failed"}
  val root=RootShell.isAvailable(); val tcp=if(root) RootShell.currentTcp().ifBlank { "Unknown" } else "No root"
  return EngineReport(net,dns,ping,TrafficStats.getTotalRxBytes(),TrafficStats.getTotalTxBytes(),root,tcp)
 }
}
