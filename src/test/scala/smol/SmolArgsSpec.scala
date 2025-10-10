package smol

import org.scalatest.funsuite.AnyFunSuite

class SmolArgsSpec extends AnyFunSuite:

  test("parse --port and --no-log and --dir/--host") {
    val cfg = Smol.parseArgs(Array("--port", "8088", "--no-log", "--dir", "site", "--host", "0.0.0.0"))
    assert(cfg.port == 8088)
    assert(!cfg.logEnabled)
    assert(cfg.dir == "site")
    assert(cfg.host == "0.0.0.0")

    val cfg2 = Smol.parseArgs(Array("--port=9099"))
    assert(cfg2.port == 9099)
  }
