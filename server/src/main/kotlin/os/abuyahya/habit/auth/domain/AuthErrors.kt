package os.abuyahya.habit.auth.domain

import os.abuyahya.habit.errors.DomainException

class EmailTakenException : DomainException("An account with this email already exists")

/** Same error for "no such email" and "wrong password", so nobody can check which emails are registered. */
class InvalidCredentialsException : DomainException("Email or password is wrong")
