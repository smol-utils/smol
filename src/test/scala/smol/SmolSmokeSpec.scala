package smol

import org.scalatest.funsuite.AnyFunSuite
import java.nio.file.Files

class SmolSmokeSpec extends AnyFunSuite with TestSupport:

  test("placeholder (tests enabled in PR3)") {
    // Tests will be enabled when Config/Logger/Clock are added
  }

  // TODO: Enable in PR3 when Config is added
  /*
  test("GET / serves index.html (wiring sanity)") {
    withTempSite { root =>
      Files.writeString(root.resolve("index.html"), "<h1>home</h1>")
      val s = Smol.start(Smol.Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false))
      try
        val base = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, body) = httpGet(s"$base/")
        assert(status == 200)
        assert(body.contains("home"))
      finally s.stop(0)
    }
  }

  test("GET /missing.html -> 404 from SimpleFileServer") {
    withTempSite { root =>
      val s = Smol.start(Smol.Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false))
      try
        val base = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, _) = httpGet(s"$base/missing.html")
        assert(status == 404)
      finally s.stop(0)
    }
  }
  */
