ThisBuild / scalaVersion := "3.7.2"

lazy val root = (project in file("."))
  .settings(
    name := "smol",
    organization := "com.example",
    Test / fork := true,
    Test / javaOptions += "--add-modules=jdk.httpserver",
    libraryDependencies ++= Seq(
      "org.scalatest" %% "scalatest" % "3.2.19" % Test
    )
  )

lazy val generateOut = taskKey[Unit]("Create a tiny demo site in out/")

generateOut := {
  import java.nio.file.{Files, Paths}
  def write(p: String, s: String) = Files.writeString(Paths.get(p), s)

  val dir = "out"
  Files.createDirectories(Paths.get(s"$dir/css"))
  Files.createDirectories(Paths.get(s"$dir/js"))

  write(s"$dir/index.html", "<!doctype html><meta charset=utf-8><h1>smol</h1>")
  write(s"$dir/css/site.css", "body{font:16px system-ui}")
  write(s"$dir/js/site.js", "console.log('smol ok')")
  streams.value.log.info("Wrote demo site to ./out")
}
