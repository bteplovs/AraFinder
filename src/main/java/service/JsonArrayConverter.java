package service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.sql2o.converters.Converter;
import org.sql2o.converters.ConverterException;

import java.lang.reflect.Type;
import java.util.Set;


/**
 * Utility class for converting between JSON array strings and {@link Set} of {@link String}.
 * extends Sql2o's {@link Converter} to be used in {@link org.sql2o.Sql2o}
 */
public class JsonArrayConverter implements Converter<Set<String>> {

    /**
     * Converts a JSON array string into a set of strings.
     *
     * @param o the JSON array string to convert
     * @return a set of strings parsed from the JSON array
     */
    @Override
    public Set<String> convert(Object o) throws ConverterException {
        Gson gson = new Gson();

        Type setType = new TypeToken<Set<String>>(){}.getType();

        return gson.fromJson((String) o, setType);
    }


    /**
     * Converts a list of strings into a JSON array string.
     *
     * @param strings the list of strings to convert
     * @return a JSON string representing the list as a JSON array
     */
    @Override
    public Object toDatabaseParam(Set<String> strings) {
        Gson gson = new Gson();

        return gson.toJson(strings);
    }
}
