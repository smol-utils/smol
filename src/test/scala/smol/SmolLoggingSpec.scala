package smol

import org.scalatest.funsuite.AnyFunSuite
import java.nio.file.Files

class SmolLoggingSpec extends AnyFunSuite with TestSupport:

  test("placeholder (tests enabled in PR3)") {
    // Tests will be enabled when Logger/Clock/Config are added
  }

  // TODO: Enable in PR3 when Logger, Clock, and Config are added
  /*
  test("logging on/off and deterministic timing with Fixed clock") {
    withTempSite { root =>
      Files.writeString(root.resolve("about.html"), "log")
      val buf = new StringBuilder
      val logger = new Smol.Logger { def log(m: => String): Unit = buf.append(m).append('\n') }
      val clock  = Smol.Clock.Fixed(startNanos = 0L, stepNanos = 1_000_000L)

      val s1 = Smol.start(Smol.Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = true), logger, clock)
      try
        val base = s"http://127.0.0.1:${s1.getAddress.getPort}"
        val _ = httpGet(s"$base/about")
        assert(buf.toString.contains("[REQ]"))
        assert(buf.toString.contains("[END]"))
      finally s1.stop(0)

      buf.clear()
      val s2 = Smol.start(Smol.Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false), logger, clock)
      try
        val base = s"http://127.0.0.1:${s2.getAddress.getPort}"
        val _ = httpGet(s"$base/about")
        assert(buf.isEmpty)
      finally s2.stop(0)
    }
  }
  */
