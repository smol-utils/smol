package smol

@main def runServer(args: String*): Unit =
  val config = Smol.parseArgs(args.toArray)
  val root   = java.nio.file.Path.of(config.dir)

  // Validate directory exists
  if !java.nio.file.Files.exists(root) then
    System.err.println(s"Error: Directory does not exist: ${config.dir}")
    System.err.println(s"")
    System.err.println(s"Options:")
    System.err.println(s"  1. Create the directory: mkdir -p ${config.dir}")
    System.err.println(s"  2. Specify a different directory: --dir <path>")
    System.exit(1)

  println("Starting smol server...")
  val server = Smol.start(config)

  // Block forever (until Ctrl-C)
  try Thread.currentThread().join()
  finally server.stop(0)
