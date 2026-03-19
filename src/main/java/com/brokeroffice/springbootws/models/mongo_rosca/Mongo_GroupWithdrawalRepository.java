package com.brokeroffice.springbootws.models.mongo_rosca;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface Mongo_GroupWithdrawalRepository extends MongoRepository<Mongo_GroupWithdrawalApprovals, String> {

    Mongo_GroupWithdrawalApprovals findByGroupId(String id);
    Optional<Mongo_GroupWithdrawalApprovals> findByRequestId(String requestId);

}
