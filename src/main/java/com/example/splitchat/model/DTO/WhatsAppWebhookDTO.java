package com.example.splitchat.model.DTO;

import lombok.Data;
import java.util.List;

@Data
public class WhatsAppWebhookDTO {

    private String object;
    private List<Entry> entry;

    @Data
    public static class Entry {
        private String id;
        private List<Change> changes;
    }

    @Data
    public static class Change {
        private Value value;
        private String field;
    }

    @Data
    public static class Value {

        private String messaging_product;
        private Metadata metadata;

        // This is sender profile info
        private List<SenderContact> contacts;

        private List<Message> messages;
        
        private List<Status> statuses;
    }

    @Data
    public static class Status {

        private String id;
        private String status;          // sent / delivered / failed
        private String timestamp;
        private String recipient_id;
        private List<Error> errors;
    }
    
    @Data
    public static class Error {
        private Integer code;
        private String title;
        private String message;
    }
    
    
    @Data
    public static class Metadata {
        private String display_phone_number;
        private String phone_number_id;
    }

    // This is contact info of sender
    @Data
    public static class SenderContact {
        private Profile profile;
        private String wa_id;
    }

    @Data
    public static class Profile {
        private String name;
    }

    @Data
    public static class Message {
        private String from;
        private String id;
        private String timestamp;
        private String type;

        private Text text;

        // Only present when type = contacts
        private List<Contact> contacts;
        
        //Only present when type = interactive
        private Interactive interactive;
        
        //only present in approved template
        private Button button;

    }
    
    @Data
    public static class Button {
        private String text;
        private String payload;
    }

    @Data
    public static class Text {
        private String body;
    }

    // This is contact card sent inside message
    @Data
    public static class Contact {
        private Name name;
        private List<Phone> phones;
    }

    @Data
    public static class Name {
        private String first_name;
        private String middle_name;
        private String last_name;
        private String formatted_name;
    }

    @Data
    public static class Phone {
        private String phone;
        private String wa_id;
        private String type;
    }
    
    @Data
    public static class Interactive {
        private String type;
        private ButtonReply button_reply;
    }

    @Data
    public static class ButtonReply {
        private String id;
        private String title;
    }
}
