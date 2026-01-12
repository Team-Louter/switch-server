package kr.it.louter.domain.file.exception;

import kr.it.louter.global.exception.ServerLogicException;

public class FileStorageException extends ServerLogicException {
    public FileStorageException(String message) {
        super(message);
    }
}
