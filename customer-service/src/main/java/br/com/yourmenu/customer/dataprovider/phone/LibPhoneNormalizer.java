package br.com.yourmenu.customer.dataprovider.phone;

import br.com.yourmenu.customer.core.gateway.PhoneNormalizer;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import org.springframework.stereotype.Component;

@Component
public class LibPhoneNormalizer implements PhoneNormalizer {

    private final PhoneNumberUtil phoneUtil =
            PhoneNumberUtil.getInstance();

    @Override
    public String normalize(String phone) {
        try {
            var number = phoneUtil.parse(phone, null);

            if (!phoneUtil.isValidNumber(number)) {
                throw new IllegalArgumentException("Invalid phone number");
            }

            return phoneUtil.format(
                    number,
                    PhoneNumberUtil.PhoneNumberFormat.E164
            );

        } catch (NumberParseException exception) {
            throw new IllegalArgumentException(
                    "Invalid phone number",
                    exception
            );
        }
    }
}