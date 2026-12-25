package com.xeno.turbonet

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import java.util.concurrent.Executors

class MainActivity:Activity(){
 private val worker=Executors.newSingleThreadExecutor(); private lateinit var info:TextView
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  window.statusBarColor=Color.rgb(5,12,24); window.navigationBarColor=Color.rgb(5,12,24)
  val page=LinearLayout(this); page.orientation=LinearLayout.VERTICAL; page.setPadding(24,28,24,24); page.setBackgroundColor(Color.rgb(5,12,24))
  val scroll=ScrollView(this); val body=LinearLayout(this); body.orientation=LinearLayout.VERTICAL
  fun label(s:String,size:Float,color:Int=Color.WHITE)=TextView(this).apply{ text=s;textSize=size;setTextColor(color);setPadding(0,10,0,10) }
  body.addView(label("XENO / TURBO NET",26f,Color.rgb(65,190,255))); body.addView(label("NETWORK PERFORMANCE CONTROL",12f,Color.LTGRAY))
  body.addView(label("SIX ENGINE MODULES",17f,Color.rgb(65,190,255)))
  val modules=listOf("01  SPEED CORE — TCP tuning / BBR check","02  DNS BOOST — DNS lookup diagnostics","03  ROUTE ENGINE — active network detection","04  GAME TURBO — latency monitoring","05  SIGNAL ENGINE — Wi-Fi / mobile transport","06  PACKET ENGINE — traffic counters")
  modules.forEach { body.addView(label(it,14f)) }
  val master=Button(this); master.text="MASTER TURBO: MONITOR"; master.setOnClickListener{master.text="MASTER TURBO: ACTIVE MONITORING"; refresh()}; body.addView(master)
  val run=Button(this); run.text="RUN NETWORK DIAGNOSTICS"; run.setOnClickListener{refresh()}; body.addView(run)
  val bbr=Button(this); bbr.text="TRY ENABLE BBR (ROOT)"; bbr.setOnClickListener{worker.execute{val r=RootShell.enableBbr();runOnUiThread{info.text="BBR result: "+r.output}}};body.addView(bbr)
  info=label("Ready. Run diagnostics to inspect your connection.",14f,Color.LTGRAY);body.addView(info)
  scroll.addView(body);page.addView(scroll);setContentView(page);refresh()
 }
 private fun refresh(){worker.execute{val r=EngineController(this).inspect();val s="Network: "+r.network+"\nRoot: "+(if(r.root)"AVAILABLE" else "NOT AVAILABLE")+"\nTCP congestion: "+r.tcp+"\nDNS lookup: "+r.dns+"\nReachability probe: "+r.ping+"\nTotal RX: "+r.rx+" bytes\nTotal TX: "+r.tx+" bytes\n\nDiagnostics only: actual speed depends on carrier, signal and congestion.";runOnUiThread{info.text=s}}}
}
