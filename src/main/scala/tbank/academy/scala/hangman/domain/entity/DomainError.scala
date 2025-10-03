package tbank.academy.scala.hangman.domain.entity

sealed trait DomainError extends Throwable

sealed trait SetupError extends DomainError

case class ConfigError(error: io.circe.Error) extends SetupError

sealed trait GameError extends DomainError

case object InvalidInput extends GameError
