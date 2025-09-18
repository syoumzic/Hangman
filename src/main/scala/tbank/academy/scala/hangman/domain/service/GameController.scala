package tbank.academy.scala.hangman.domain.service

trait GameController[F[_]] {
    val IGiveUp: String
    
    def nextInput: F[Option[String]]
    
    def wrongInput: F[Unit]
    
    def updateCurrentWord(currentWord: String): F[Unit]
    
    def incorrectLetter(gallowsState: Int): F[Unit]
    
    def win(guessedWord: String): F[Unit]
    
    def lose(currentWord: String, guessedWord: String): F[Unit]
    
    def giveUp(guessedWord: String): F[Unit]
}
