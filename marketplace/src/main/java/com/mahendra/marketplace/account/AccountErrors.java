package com.mahendra.marketplace.account;

class InvalidInput extends RuntimeException {
    InvalidInput(String message) { super(message); }
}
class InvalidToken extends RuntimeException {}
class NotFound extends RuntimeException {}
class DuplicateAccount extends RuntimeException {}
