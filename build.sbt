ThisBuild / scalaVersion := "3.7.2"

Compile / console / initialCommands := "import smol._"

libraryDependencies ++= Seq(
  "org.scalatest" %% "scalatest" % "3.2.19" % Test
)

