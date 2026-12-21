package br.com.yourmenu.customer.entrypoint.controller.validation;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneNumberValidator implements ConstraintValidator<ValidPhoneNumber, String> {

    private final PhoneNumberUtil phoneUtil =
            PhoneNumberUtil.getInstance();

    @Override
    public boolean isValid(
            String phone,
            ConstraintValidatorContext context) {

        if (phone == null || phone.isBlank()) {
            return true;
        }

        try {
            var number = phoneUtil.parse(phone, null);

            return phoneUtil.isValidNumber(number);

        } catch (NumberParseException exception) {
            return false;
        }
    }
}
