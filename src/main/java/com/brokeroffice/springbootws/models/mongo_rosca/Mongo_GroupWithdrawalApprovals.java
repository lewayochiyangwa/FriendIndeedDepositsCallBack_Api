package com.brokeroffice.springbootws.models.mongo_rosca;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;


@Document(collection = "group_withdrawal_approval")

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Mongo_GroupWithdrawalApprovals {
    @Id
    private String id;
    private String userId;
    private String requestId;
    private String groupId;

    private int likes = 0; // Added to track total likes
    private int totalGroupMembers = 0;
    private List<String> likedBy = new ArrayList<>(); // Tracks user IDs who liked

}
