package com.test.webServerApp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "Message", schema = "public")
@NamedQuery(name = "Message.findAll", query = "SELECT m FROM Message m")
public class Message {

    @Id
    @SequenceGenerator(name="MESSAGE_ID_GENERATOR", sequenceName="MESSAGE_SEQ", allocationSize=1)
    @GeneratedValue(strategy=GenerationType.SEQUENCE, generator="MESSAGE_ID_GENERATOR")
    private Long id;
    private String heading;

    @Column(length = 5000)
    private String description;

    @Column(name="creation_date")
    private LocalDateTime creationDate;

}
