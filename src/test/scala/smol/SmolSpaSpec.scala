package smol

import org.scalatest.funsuite.AnyFunSuite
import java.nio.file.Files

class SmolSpaSpec extends AnyFunSuite with TestSupport:

  test("--spa flag is parsed into Config") {
    val c = Smol.parseArgs(Array("--spa"))
    assert(c.spa)
    assert(!Smol.parseArgs(Array.empty[String]).spa)
  }

  test("spa mode serves index.html for unmatched extensionless routes") {
    withTempSite { root =>
      Files.writeString(root.resolve("index.html"), "SPA SHELL")
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false, spa = true))
      try
        val base              = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, body) = httpGet(s"$base/users/123")
        assert(status == 200)
        assert(body.contains("SPA SHELL"))
      finally s.stop(0)
    }
  }

  test("spa mode still prefers an existing .html alias over the fallback") {
    withTempSite { root =>
      Files.writeString(root.resolve("index.html"), "SPA SHELL")
      Files.writeString(root.resolve("about.html"), "REAL ABOUT")
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false, spa = true))
      try
        val base         = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (_, _, body) = httpGet(s"$base/about")
        assert(body.contains("REAL ABOUT"))
      finally s.stop(0)
    }
  }

  test("without spa mode, unmatched extensionless routes still 404") {
    withTempSite { root =>
      Files.writeString(root.resolve("index.html"), "SPA SHELL")
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false))
      try
        val base           = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, _) = httpGet(s"$base/users/123")
        assert(status == 404)
      finally s.stop(0)
    }
  }

  test("spa mode does not rewrite paths with extensions (missing assets 404)") {
    withTempSite { root =>
      Files.writeString(root.resolve("index.html"), "SPA SHELL")
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false, spa = true))
      try
        val base           = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, _) = httpGet(s"$base/missing.css")
        assert(status == 404)
      finally s.stop(0)
    }
  }

  test("HEAD on a spa fallback route returns 200 with no body") {
    withTempSite { root =>
      Files.writeString(root.resolve("index.html"), "SPA SHELL")
      val s = Smol.start(Config(dir = root.toString, host = "127.0.0.1", port = 0, logEnabled = false, spa = true))
      try
        val base              = s"http://127.0.0.1:${s.getAddress.getPort}"
        val (status, _, body) = httpHead(s"$base/users/123")
        assert(status == 200)
        assert(body.isEmpty)
      finally s.stop(0)
    }
  }
