package co.fm.common.framework.common;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;

import java.util.stream.Stream;

@Log4j2
@RequiredArgsConstructor
public enum FmErrorCode {

    E202("202", "Input Parameter Error. Invalid data type. (%s)"),
    E243("243", "Required parameter is missing value. (%s)"),
    E200("200", "Input Parameter Error."),
    E201("201", "Input Parameter Error. Invalid data length. (%s)"),
    E203("203", "Input Parameter Error. Invalid correlation. (%s)"),
    E204("204", "Input Parameter Error. Invalid data value. (%s)"),
    E205("205", "Input Parameter Error. Not one-byte character. (%s)"),
    E206("206", "Input Parameter Error. Not multi-byte character. (%s)"),
    E207("207", "Input Parameter Error. Naming rule violation. (%s)"),
    E210("210", "Duplication Error to Updating. Invalid condition. (%s)"),
    E211("211", "Duplication Error to Selecting. Invalid condition. (%s)"),
    E215("215", "Input Parameter Error. Invalid file size. (%s)"),
    E216("216", "Input Parameter Error. Invalid image type. (%s)"),
    E217("217", "Input Parameter Error. Invalid image width. (%s)"),
    E218("218", "Input Parameter Error. Invalid image height. (%s)"),
    E219("219", "Invalid File Count Error. File count exceeded. (%s)"),
    E220("220", "Requested data is already registered. (%s)"),
    E221("221", "Requested data does not exist. (%s)"),
    E222("222", "Requested data does not exist. (%s)"),
    E223("223", "No master data found. (%s)"),
    E224("224", "Master data duplicated. (%s)"),
    E225("225", "Data is more than 2 records. (%s)"),
    E227("227", "No data found. (%s)"),
    E228("228", "Registration count exceeded. (%s)"),
    E229("229", "Attached file not saved. (%s)"),
    E230("230", "No Authority."),
    E231("231", "User is related to just 1 vehicle."),
    E232("232", "Service is not available in the country."),
    E234("234", "Authentication is expired. (%s)"),
    E235("235", "Service is not available."),
    E236("236", "User lockout error."),
    E238("238", "Username does not exist."),
    E239("239", "Password Incorrect."),
    E240("240", "No Permission."),
    E241("241", "Token Invalid."),
    E242("242", "No refresh token found."),
    E244("244", "Invalid HTTP Header. (%s)"),
    E245("245", "Activated records are duplicated. (%s)"),
    E246("246", "Request is invalid."),
    E248("248", "Invalid refreshToken."),
    E250("250", "Another request is in progress."),
    E251("251", "Request record has been changed."),
    E252("252", "Delay remote engine start is reserved."),
    E253("253", "Can not cancel."),
    E254("254", "The session request token already exists."),
    E255("255", "The user already exists."),
    E270("270", "URL moved."),
    E271("271", "Data Count Consistency Error."),
    E279("279", "Error(s) in each request item(s) in multi-data request."),
    E280("280", "Server Error. (%s)"),
    E281("281", "External API Error."),
    E282("282", "Failed sending SMS. (%s)"),
    E283("283", "External API error"),
    E284("284", "Request Data Count Error."),
    E285("285", "Related Data Exists Error. (%s)"),
    E305("305", "Internal API Call Error."),
    E399("399", "Server Error. (%s)"),
    E500("500", "Internal Server Error"),
    E602("602", "PIN Authentication failed."),
    E604("604", "Your vehicle ownership was expired. You need to verify ownership to access services."),
    E607("607", "Can not change user/package because sim status of TCU is not before registration."),
    E608("608", "Can not delete car profile when sim not activated."),
    E650("650", "Retry times reached %s times.");

    @Getter(onMethod_ = {@JsonCreator})
    private final String code;
    @Getter
    private final String messageTemplate;
    public static FmErrorCode of(@NonNull final String code){
        return Stream.of(FmErrorCode.values())
                .filter(c -> c.code.equals(code))
                .findFirst()
                .orElse(null);
    }

    public String messageFormatted(String... params){
        return String.format(this.messageTemplate, (Object[]) params);
    }
}
