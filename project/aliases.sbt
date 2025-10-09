// Repo-scoped sbt aliases for smol
addCommandAlias("fmt",   "scalafmtAll")
addCommandAlias("lint",  "scalafmtCheckAll")
addCommandAlias("tq",    "testQuick")
addCommandAlias("watch", "~testQuick")
addCommandAlias("dev",   "run --dir out --port 3030")
addCommandAlias("ci",    ";scalafmtCheckAll;test")
