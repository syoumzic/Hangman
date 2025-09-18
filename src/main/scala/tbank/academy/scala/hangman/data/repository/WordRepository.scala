package tbank.academy.scala.hangman.data.repository

trait WordRepository[F[_]] {
  def findAll: F[List[String]]
}
