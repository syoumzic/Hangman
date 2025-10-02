package tbank.academy.scala.hangman.domain.entity

sealed trait DomainError extends Error

case object InvalidInput extends DomainError
