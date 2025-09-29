package tbank.academy.scala.hangman.data.repository

import cats.data.NonEmptyList

trait WordRepository[F[_]] {
  def findAll: F[NonEmptyList[String]]
}
