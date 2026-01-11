package kr.it.louter.domain.file.exception;

import kr.it.louter.global.exception.NotFoundException;

public class FileNotFoundException extends NotFoundException {
    public FileNotFoundException(String message) {
        super(message);
    }
}
