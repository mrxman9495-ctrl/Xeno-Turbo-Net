package com.xeno.turbonet

data class RootResult(val success: Boolean, val output: String)
object RootShell {
 fun isAvailable(): Boolean = run("id").let { it.success && it.output.contains("uid=0") }
 fun algorithms(): String = run("cat /proc/sys/net/ipv4/tcp_available_congestion_control").output
 fun currentTcp(): String = run("cat /proc/sys/net/ipv4/tcp_congestion_control").output
 fun enableBbr(): RootResult {
  if (!algorithms().split(Regex("\\s+")).contains("bbr")) return RootResult(false,"BBR not supported by this kernel")
  return run("echo bbr > /proc/sys/net/ipv4/tcp_congestion_control")
 }
 private fun run(command: String): RootResult = try {
  val p=Runtime.getRuntime().exec(arrayOf("su","-c",command)); val out=p.inputStream.bufferedReader().readText(); val err=p.errorStream.bufferedReader().readText(); val code=p.waitFor()
  RootResult(code==0,(out+"\n"+err).trim())
 } catch(e: Exception) { RootResult(false,e.message ?: "Root unavailable") }
}
