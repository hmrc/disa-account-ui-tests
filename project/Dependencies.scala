import sbt.*

object Dependencies {

  val test: Seq[ModuleID] = Seq(
    "ch.qos.logback"       % "logback-classic"     % "1.5.38" % Test,
    "org.scalatest"       %% "scalatest"           % "3.2.20" % Test,
    "uk.gov.hmrc"         %% "ui-test-runner"      % "0.54.0" % Test,
    "uk.gov.hmrc"         %% "api-test-runner"     % "0.10.0" % Test,
    "uk.gov.hmrc"         %% "domain-test-play-30" % "13.0.0" % Test,
    "com.vladsch.flexmark" % "flexmark-all"        % "0.64.8" % Test
  )
}
