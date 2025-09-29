package tbank.academy.scala.hangman.domain.service

trait GameController[F[_]] {
  def nextInput: F[String]

  def wrongInput: F[Unit]

  def showProgress: F[Unit]

  def win: F[Unit]

  def lose: F[Unit]
}
