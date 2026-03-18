package kr.it.louter.domain.fcm.service;

import kr.it.louter.domain.fcm.dto.request.FcmMessageRequest;

import java.util.List;

public interface FirebaseService {
    void sendBatch(List<FcmMessageRequest> requests);
}
