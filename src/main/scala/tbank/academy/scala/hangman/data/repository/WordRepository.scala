package tbank.academy.scala.hangman.data.repository

import cats.data.NonEmptyList

trait WordRepository {
  def findAll: NonEmptyList[String]
}
