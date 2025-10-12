ThisBuild / organization     := "t-academy"
ThisBuild / organizationName := "T-Bank"
ThisBuild / version          := "0.1"

ThisBuild / scalaVersion                                  := "3.6.4"
ThisBuild / scalafixDependencies += "org.typelevel"       %% "typelevel-scalafix" % "0.5.0"
ThisBuild / scalafixDependencies += "com.github.vovapolu" %% "scaluzzi"           % "0.1.23"
ThisBuild / semanticdbEnabled                             := true
ThisBuild / scalacOptions ++= Seq(
  "-Wnonunit-statement",
  "-feature",
  "-deprecation",
  "-unchecked"
)

lazy val root = project in file(".") settings (
  name := "hw1-hangman",
  libraryDependencies ++= List(
    "org.scalatest" %% "scalatest"     % "3.2.19" % Test,
    "org.typelevel" %% "cats-effect"   % "3.6.3",
    "io.circe"      %% "circe-config"  % "0.10.2",
    "io.circe"      %% "circe-generic" % "0.14.15"
  ),
  fork := false,
  scalacOptions ++= {
    CrossVersion.partialVersion(scalaVersion.value) match {
      case Some((3, _)) => List(
          "-no-indent"
        )
      case _ => List.empty
    }
  }
)
