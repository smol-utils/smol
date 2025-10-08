package smol

@main def runServer(): Unit =
  println("Starting smol server...")
  val server = Smol.startBasic(dir = "out", port = 3030, log = true)

  // Block forever (until Ctrl-C)
  try Thread.currentThread().join()
  finally server.stop(0)
