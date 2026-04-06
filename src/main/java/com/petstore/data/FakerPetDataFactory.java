package com.petstore.data;

import com.github.javafaker.Faker;
import com.petstore.enums.PetStatus;
import com.petstore.models.Category;
import com.petstore.models.Pet;
import com.petstore.models.Tag;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * JavaFaker-based implementation of {@link PetDataFactory}.
 * Each instance holds its own Faker for thread safety in parallel execution.
 */
public class FakerPetDataFactory implements PetDataFactory {

    private final Faker faker;

    public FakerPetDataFactory() {
        this.faker = new Faker();
    }

    private String uniqueName() {
        return faker.animal().name() + "-" + UUID.randomUUID().toString().substring(0, 6);
    }

    private String photoUrl() {
        return "https://example.com/photos/" + UUID.randomUUID();
    }

    private PetStatus randomStatus() {
        PetStatus[] statuses = PetStatus.values();
        return statuses[ThreadLocalRandom.current().nextInt(statuses.length)];
    }

    @Override
    public Pet randomPet() {
        return Pet.builder()
                .id(randomId())
                .name(uniqueName())
                .category(randomCategory())
                .photoUrls(List.of(photoUrl()))
                .tags(List.of(randomTag()))
                .status(randomStatus().getValue())
                .build();
    }

    @Override
    public Pet petWithStatus(String status) {
        return Pet.builder()
                .id(randomId())
                .name(uniqueName())
                .category(randomCategory())
                .photoUrls(List.of(photoUrl()))
                .tags(List.of(randomTag()))
                .status(status)
                .build();
    }

    @Override
    public Pet petWithId(long id) {
        return Pet.builder()
                .id(id)
                .name(uniqueName())
                .category(randomCategory())
                .photoUrls(List.of(photoUrl()))
                .tags(List.of(randomTag()))
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet minimalPet() {
        return Pet.builder()
                .name(uniqueName())
                .photoUrls(List.of(photoUrl()))
                .build();
    }

    @Override
    public Pet petWithoutName() {
        return Pet.builder()
                .id(randomId())
                .photoUrls(List.of(photoUrl()))
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithoutPhotoUrls() {
        return Pet.builder()
                .id(randomId())
                .name(faker.animal().name())
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithEmptyName() {
        return Pet.builder()
                .id(randomId())
                .name("")
                .photoUrls(List.of(photoUrl()))
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithEmptyPhotoUrls() {
        return Pet.builder()
                .id(randomId())
                .name(faker.animal().name())
                .photoUrls(Collections.emptyList())
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithSpecialCharacters() {
        return Pet.builder()
                .id(randomId())
                .name("Test<Pet>&\"Special'Chars!@#$%^*()")
                .photoUrls(List.of(photoUrl()))
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithLongName() {
        return Pet.builder()
                .id(randomId())
                .name("A".repeat(500))
                .photoUrls(List.of(photoUrl()))
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithMultiplePhotoUrls() {
        return Pet.builder()
                .id(randomId())
                .name(uniqueName())
                .photoUrls(Arrays.asList(photoUrl(), photoUrl(), photoUrl(), photoUrl(), photoUrl()))
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithMultipleTags() {
        return Pet.builder()
                .id(randomId())
                .name(uniqueName())
                .photoUrls(List.of(photoUrl()))
                .tags(Arrays.asList(
                        Tag.builder().id(ThreadLocalRandom.current().nextLong(1, 1000)).name("tag-1").build(),
                        Tag.builder().id(ThreadLocalRandom.current().nextLong(1, 1000)).name("tag-2").build(),
                        Tag.builder().id(ThreadLocalRandom.current().nextLong(1, 1000)).name("tag-3").build()
                ))
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithCategory(String categoryName) {
        return Pet.builder()
                .id(randomId())
                .name(uniqueName())
                .category(Category.builder()
                        .id(ThreadLocalRandom.current().nextLong(1, 100))
                        .name(categoryName)
                        .build())
                .photoUrls(List.of(photoUrl()))
                .tags(List.of(randomTag()))
                .status(PetStatus.AVAILABLE.getValue())
                .build();
    }

    @Override
    public Pet petWithIdAndStatus(long id, String status) {
        return Pet.builder()
                .id(id)
                .name(uniqueName())
                .category(randomCategory())
                .photoUrls(List.of(photoUrl()))
                .tags(List.of(randomTag()))
                .status(status)
                .build();
    }

    @Override
    public List<Tag> namedTags(String... tagNames) {
        return Arrays.stream(tagNames)
                .map(name -> Tag.builder()
                        .id(ThreadLocalRandom.current().nextLong(1, 1000))
                        .name(name)
                        .build())
                .toList();
    }

    @Override
    public List<String> photoUrls(int count) {
        return java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> photoUrl())
                .toList();
    }

    @Override
    public Category categoryWithName(String name) {
        return Category.builder()
                .id(ThreadLocalRandom.current().nextLong(1, 100))
                .name(name)
                .build();
    }

    @Override
    public Category randomCategory() {
        return Category.builder()
                .id(ThreadLocalRandom.current().nextLong(1, 100))
                .name(faker.animal().name() + "-category")
                .build();
    }

    @Override
    public Tag randomTag() {
        return Tag.builder()
                .id(ThreadLocalRandom.current().nextLong(1, 1000))
                .name("tag-" + faker.lorem().word())
                .build();
    }

    // ==================== Raw JSON payloads ====================

    @Override
    public String emptyJsonPayload() {
        return "{}";
    }

    @Override
    public String malformedJsonPayload() {
        return "{invalid json body}";
    }

    @Override
    public String nullJsonPayload() {
        return "";
    }

    @Override
    public String petPayloadWithNullFields() {
        return "{\"id\": null, \"name\": null, \"photoUrls\": null, \"status\": \"available\"}";
    }

    @Override
    public long randomId() {
        return ThreadLocalRandom.current().nextLong(100000, 999999999);
    }

    @Override
    public long nonExistentId() {
        return Long.MAX_VALUE - ThreadLocalRandom.current().nextLong(1, 10000);
    }
}
