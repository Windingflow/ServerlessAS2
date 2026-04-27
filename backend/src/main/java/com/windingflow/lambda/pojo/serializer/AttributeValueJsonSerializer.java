package com.windingflow.lambda.pojo.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * @author xiaojunfeng
 * @description
 * @date 2023/4/13
 */
public class AttributeValueJsonSerializer extends JsonSerializer<AttributeValue> {

    @Override
    public void serialize(AttributeValue attributeValue, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        if (attributeValue.s() != null) {
            jsonGenerator.writeString(attributeValue.s());
        } else if (attributeValue.n() != null) {
            try {
                jsonGenerator.writeNumber(new BigDecimal(attributeValue.n()));
            } catch (NumberFormatException e) {
                jsonGenerator.writeString(attributeValue.n());
            }
        } else if (attributeValue.bool() != null) {
            jsonGenerator.writeBoolean(attributeValue.bool());
        } else if (attributeValue.m() != null) {
            jsonGenerator.writeStartObject();
            attributeValue.m().forEach((key, value) -> {
                try {
                    jsonGenerator.writeFieldName(key);
                    jsonGenerator.writeObject(value);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            jsonGenerator.writeEndObject();
        } else if (attributeValue.l() != null) {
            jsonGenerator.writeStartArray();
            attributeValue.l().forEach(value -> {
                try {
                    jsonGenerator.writeObject(value);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            jsonGenerator.writeEndArray();
        } else if (attributeValue.bs() != null) {
            // do nothing
        } else if (attributeValue.ns() != null) {
            jsonGenerator.writeStartArray();
            attributeValue.ns().forEach(value -> {
                try {
                    jsonGenerator.writeNumber(new BigDecimal(value));
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            jsonGenerator.writeEndArray();
        } else if (attributeValue.ss() != null) {
            jsonGenerator.writeStartArray();
            attributeValue.ss().forEach(value->{
                try {
                    jsonGenerator.writeString(value);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
            jsonGenerator.writeEndArray();
        } else if (attributeValue.nul() != null) {
            jsonGenerator.writeNull();
        }
    }
}
