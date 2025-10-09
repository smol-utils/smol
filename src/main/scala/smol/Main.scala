package smol

@main def runServer(): Unit =
  println("Starting smol server...")
  val server = Smol.start(Config(dir = "out", port = 3030, logEnabled = true))

  // Block forever (until Ctrl-C)
  try Thread.currentThread().join()
  finally server.stop(0)
