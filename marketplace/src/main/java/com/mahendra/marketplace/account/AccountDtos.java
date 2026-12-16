package com.mahendra.marketplace.account;

import jakarta.validation.constraints.*;
import java.util.List;

final class AccountDtos {
    private AccountDtos() {}
    record Register(@NotBlank @Email @Size(max = 254) String email,
                    @NotBlank @Size(max = 256) String password,
                    @NotNull Role role) {}
    record EmailRequest(@NotBlank @Email @Size(max = 254) String email) {}
    record Login(@NotBlank @Email @Size(max = 254) String email, @NotBlank @Size(max = 256) String password) {}
    record Verify(@NotBlank @Size(max = 128) String token) {}
    record Reset(@NotBlank @Size(max = 128) String token, @NotBlank @Size(max = 256) String password) {}
    record Profile(@Size(max = 120) String name, @Size(max = 40) String phone,
                   @NotNull Boolean marketingEmail, @NotNull Boolean marketingEmailConsent) {}
    record AddressInput(@NotBlank @Size(max = 80) String label, @NotBlank @Size(max = 200) String line1,
                        @Size(max = 200) String line2, @NotBlank @Size(max = 120) String city,
                        @Size(max = 120) String region, @Size(max = 40) String postalCode,
                        @NotBlank @Size(max = 120) String country) {}
    record AddressView(Long id, String label, String line1, String line2, String city,
                       String region, String postalCode, String country) {}
    record AccountView(String email, Role role, String name, String phone, boolean marketingEmail,
                       boolean marketingEmailConsent, List<AddressView> addresses) {}
}
