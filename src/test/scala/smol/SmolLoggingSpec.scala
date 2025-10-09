package smol

import org.scalatest.funsuite.AnyFunSuite
import java.nio.file.Files

class SmolLoggingSpec extends AnyFunSuite with TestSupport:

  test("logging on/off") {
    withTempSite { root =>
      Files.writeString(root.resolve("about.html"), "log")
      val buf = new StringBuilder
      val logger = new Logger { def log(m: => String): Unit = buf.append(m).append('\n') }

      val s1 = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = true), logger)
      try
        val base = s"http://127.0.0.1:${s1.getAddress.getPort}"
        val _ = httpGet(s"$base/about")
        assert(buf.toString.contains("[REQ]"))
        assert(buf.toString.contains("[END]"))
      finally s1.stop(0)

      buf.clear()
      val s2 = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false), logger)
      try
        val base = s"http://127.0.0.1:${s2.getAddress.getPort}"
        val _ = httpGet(s"$base/about")
        assert(buf.isEmpty)
      finally s2.stop(0)
    }
  }
