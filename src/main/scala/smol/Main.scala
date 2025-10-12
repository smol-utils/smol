package smol

@main def runServer(args: String*): Unit =
  val config = Smol.parseArgs(args.toArray)
  val root   = java.nio.file.Path.of(config.dir)

  // Validate directory exists
  if !java.nio.file.Files.exists(root) then
    System.err.println(s"""Error: Directory does not exist: ${config.dir}

Options:
  1. Create the directory: mkdir -p ${config.dir}
  2. Specify a different directory: --dir <path>

(Default directory: out)""")
    System.exit(1)

  val server = Smol.start(config)

  // Print clickable URL (terminals recognize URLs on their own line)
  val actualPort = server.getAddress.getPort
  println(s"\nServer running at http://${config.host}:${actualPort}\n")
  println(s"Serving: ${root.toAbsolutePath}")
  println("Press Ctrl-C to stop\n")

  // Block forever (until Ctrl-C)
  try Thread.currentThread().join()
  catch case _: InterruptedException => () // Ctrl-C pressed, exit gracefully
  finally server.stop(0)
