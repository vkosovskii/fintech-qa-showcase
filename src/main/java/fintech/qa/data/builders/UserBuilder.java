package fintech.qa.data.builders;

import lombok.Builder;
import lombok.Data;
import net.datafaker.Faker;

import java.util.UUID;

/**
 * Builder for User test data.
 * Uses DataFaker for realistic test data generation.
 */
public class UserBuilder {

    private static final Faker faker = new Faker();

    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String password;
    private String phone;
    private UserRole role = UserRole.USER;
    private boolean verified = false;
    private boolean kycCompleted = false;

    private UserBuilder() {
    }

    public static UserBuilder aUser() {
        return new UserBuilder();
    }

    /**
     * Create user with random data.
     */
    public static UserBuilder randomUser() {
        return new UserBuilder()
                .withRandomEmail()
                .withRandomName()
                .withRandomPassword()
                .withRandomPhone();
    }

    public UserBuilder id(String id) {
        this.id = id;
        return this;
    }

    public UserBuilder email(String email) {
        this.email = email;
        return this;
    }

    public UserBuilder withRandomEmail() {
        this.email = faker.internet().emailAddress();
        return this;
    }

    public UserBuilder firstName(String firstName) {
        this.firstName = firstName;
        return this;
    }

    public UserBuilder lastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public UserBuilder withRandomName() {
        this.firstName = faker.name().firstName();
        this.lastName = faker.name().lastName();
        return this;
    }

    public UserBuilder password(String password) {
        this.password = password;
        return this;
    }

    public UserBuilder withRandomPassword() {
        this.password = faker.internet().password(12, 20, true, true, true);
        return this;
    }

    public UserBuilder phone(String phone) {
        this.phone = phone;
        return this;
    }

    public UserBuilder withRandomPhone() {
        this.phone = faker.phoneNumber().cellPhone();
        return this;
    }

    public UserBuilder role(UserRole role) {
        this.role = role;
        return this;
    }

    public UserBuilder asAdmin() {
        this.role = UserRole.ADMIN;
        return this;
    }

    public UserBuilder asTrader() {
        this.role = UserRole.TRADER;
        return this;
    }

    public UserBuilder verified() {
        this.verified = true;
        return this;
    }

    public UserBuilder verified(boolean verified) {
        this.verified = verified;
        return this;
    }

    public UserBuilder kycCompleted() {
        this.kycCompleted = true;
        return this;
    }

    public UserBuilder kycCompleted(boolean kycCompleted) {
        this.kycCompleted = kycCompleted;
        return this;
    }

    public User build() {
        return User.builder()
                .id(id != null ? id : UUID.randomUUID().toString())
                .email(email)
                .firstName(firstName)
                .lastName(lastName)
                .password(password)
                .phone(phone)
                .role(role)
                .verified(verified)
                .kycCompleted(kycCompleted)
                .build();
    }

    @Data
    @Builder
    public static class User {
        private String id;
        private String email;
        private String firstName;
        private String lastName;
        private String password;
        private String phone;
        private UserRole role;
        private boolean verified;
        private boolean kycCompleted;

        public String getFullName() {
            return firstName + " " + lastName;
        }
    }

    public enum UserRole {
        USER, TRADER, ADMIN, SUPPORT
    }
}