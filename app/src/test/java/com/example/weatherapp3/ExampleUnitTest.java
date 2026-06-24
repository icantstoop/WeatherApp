package com.example.weatherapp3;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Запускаются на JVM без эмулятора: Run → ExampleUnitTest в Android Studio.
 */
public class ExampleUnitTest {

    // formatTemperature
    @Test
    public void formatTemperature_positive_hasPlusSign() {
        assertEquals("+5", WeatherUtils.formatTemperature(5));
    }

    @Test
    public void formatTemperature_negative_hasMinusSign() {
        assertEquals("-3", WeatherUtils.formatTemperature(-3));
    }

    @Test
    public void formatTemperature_zero_noSign() {
        assertEquals("0", WeatherUtils.formatTemperature(0));
    }

    @Test
    public void formatTemperature_largePositive() {
        assertEquals("+40", WeatherUtils.formatTemperature(40));
    }

    @Test
    public void formatTemperature_largNegative() {
        assertEquals("-40", WeatherUtils.formatTemperature(-40));
    }

    // getWindDirection

    @Test
    public void getWindDirection_0_isNorth() {
        assertEquals("северный", WeatherUtils.getWindDirection(0));
    }

    @Test
    public void getWindDirection_360_isNorth() {
        assertEquals("северный", WeatherUtils.getWindDirection(360));
    }

    @Test
    public void getWindDirection_90_isEast() {
        assertEquals("восточный", WeatherUtils.getWindDirection(90));
    }

    @Test
    public void getWindDirection_180_isSouth() {
        assertEquals("южный", WeatherUtils.getWindDirection(180));
    }

    @Test
    public void getWindDirection_270_isWest() {
        assertEquals("западный", WeatherUtils.getWindDirection(270));
    }

    @Test
    public void getWindDirection_45_isNorthEast() {
        assertEquals("северо-восточный", WeatherUtils.getWindDirection(45));
    }

    @Test
    public void getWindDirection_135_isSouthEast() {
        assertEquals("южно-восточный", WeatherUtils.getWindDirection(135));
    }

    @Test
    public void getWindDirection_225_isSouthWest() {
        assertEquals("южно-западный", WeatherUtils.getWindDirection(225));
    }

    @Test
    public void getWindDirection_315_isNorthWest() {
        assertEquals("северо-западный", WeatherUtils.getWindDirection(315));
    }

    @Test
    public void getWindDirection_invalid_isUnknown() {
        assertEquals("неизвестно", WeatherUtils.getWindDirection(-1));
        assertEquals("неизвестно", WeatherUtils.getWindDirection(400));
    }

    // parseTemperature

    @Test
    public void parseTemperature_validJson_returnsRoundedValue() {
        String json = "{\"main\":{\"temp\":23.6},\"wind\":{\"deg\":90,\"speed\":5}," +
                "\"weather\":[{\"description\":\"ясно\"}]}";
        assertEquals(24, WeatherUtils.parseTemperature(json));
    }

    @Test
    public void parseTemperature_negativeTemp_returnsNegative() {
        String json = "{\"main\":{\"temp\":-7.3},\"wind\":{\"deg\":0,\"speed\":2}," +
                "\"weather\":[{\"description\":\"снег\"}]}";
        assertEquals(-7, WeatherUtils.parseTemperature(json));
    }

    @Test
    public void parseTemperature_invalidJson_returnsMinValue() {
        assertEquals(Integer.MIN_VALUE, WeatherUtils.parseTemperature("not json"));
        assertEquals(Integer.MIN_VALUE, WeatherUtils.parseTemperature("{}"));
        assertEquals(Integer.MIN_VALUE, WeatherUtils.parseTemperature(null));
    }

    // parseDescription

    @Test
    public void parseDescription_validJson_returnsDescription() {
        String json = "{\"main\":{\"temp\":10},\"wind\":{\"deg\":90,\"speed\":3}," +
                "\"weather\":[{\"description\":\"облачно с прояснениями\"}]}";
        assertEquals("облачно с прояснениями", WeatherUtils.parseDescription(json));
    }

    @Test
    public void parseDescription_invalidJson_returnsNull() {
        assertNull(WeatherUtils.parseDescription("{}"));
        assertNull(WeatherUtils.parseDescription("broken"));
    }

    // parseWindSpeed

    @Test
    public void parseWindSpeed_validJson_returnsSpeed() {
        String json = "{\"main\":{\"temp\":10},\"wind\":{\"deg\":90,\"speed\":7.8}," +
                "\"weather\":[{\"description\":\"ясно\"}]}";
        assertEquals(7, WeatherUtils.parseWindSpeed(json));
    }

    @Test
    public void parseWindSpeed_invalidJson_returnsMinusOne() {
        assertEquals(-1, WeatherUtils.parseWindSpeed("{}"));
        assertEquals(-1, WeatherUtils.parseWindSpeed("bad"));
    }
}
