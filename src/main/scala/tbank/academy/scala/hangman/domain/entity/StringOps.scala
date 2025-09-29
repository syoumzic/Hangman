package tbank.academy.scala.hangman.domain.entity

implicit class StringOps(val value: String) extends AnyVal {
  def spacedOut: String = value.toList.mkString(" ")
}
