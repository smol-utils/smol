package smol

@main def runServer(): Unit =
  println("Starting smol server...")
  val server = Smol.start(Config())

  // Block forever (until Ctrl-C)
  try Thread.currentThread().join()
  finally server.stop(0)
