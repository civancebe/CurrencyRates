package com.example.currencyrates;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

public class Parser {

    public static List<CurrencyRate> parse(InputStream inputStream) throws Exception {
        List<CurrencyRate> result = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(inputStream);
        doc.getDocumentElement().normalize();

        NodeList items = doc.getElementsByTagName("item");

        for (int i = 0; i < items.getLength(); i++) {
            Node node = items.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                String code = getTagValue("targetCurrency", element);
                String rateStr = getTagValue("exchangeRate", element);
                String name = getTagValue("currencyName", element);

                if (code != null && rateStr != null) {
                    double rate = Double.parseDouble(rateStr);
                    if (name == null) {
                        name = "";
                    }
                    CurrencyRate currencyRate = new CurrencyRate(code.toUpperCase(), rate, name);
                    result.add(currencyRate);
                }
            }
        }

        return result;
    }

    private static String getTagValue(String tag, Element element) {
        NodeList list = element.getElementsByTagName(tag);
        if (list != null && list.getLength() > 0) {
            Node node = list.item(0);
            if (node != null && node.getFirstChild() != null) {
                return node.getFirstChild().getNodeValue();
            }
        }
        return null;
    }
}
