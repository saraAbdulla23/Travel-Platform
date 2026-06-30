package com.travel_service.search;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.util.List;

@Document(indexName = "travels")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelDocument {

    @Id
    private Long id;

    @Field(type = FieldType.Text)
    private String location;

    @Field(type = FieldType.Text)
    private String accommodation;

    @Field(type = FieldType.Text)
    private String transportation;

    // multi-field searchable content
    @Field(type = FieldType.Text)
    private List<String> destinations;

    @Field(type = FieldType.Text)
    private List<String> activities;

    @Field(type = FieldType.Double)
    private double price;

    @Field(type = FieldType.Integer)
    private int duration;

    // 🔥 autocomplete support field
    @Field(type = FieldType.Search_As_You_Type)
    private String suggest;
}