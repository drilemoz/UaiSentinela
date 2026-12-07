package alsistemas.uaisentinela.launcher
fun main() {
 val c="a".repeat(32)+"."+"b".repeat(64)
 check(LauncherSyncPolicy.invitationFromQr("alsistemas-sync-v1:"+c)==c)
 for (bad in listOf(c,"https://example.com/"+c,"alsistemas-sync-v2:"+c,"alsistemas-sync-v1:"+c+"\n","alsistemas-sync-v1:"+c.uppercase(),"alsistemas-sync-v1:"+c.replace('.',':'))) check(LauncherSyncPolicy.invitationFromQr(bad)==null)
 println("7 QR policy cases passed")
}
