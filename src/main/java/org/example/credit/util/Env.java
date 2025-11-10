
package org.example.credit.util;

public class Env {
    public static String get(String key) {
      String v = System.getenv(key);
      if (v == null) v = System.getProperty(key);
      return v;
    }
}
