import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class PolynomialSolver {

    public static void main(String[] args) throws Exception {

        if (args.length == 0) {
            System.out.println("Please provide JSON filename as argument");
            return;
        }

        String fileName = args[0];

        JSONParser parser = new JSONParser();
        JSONObject json = (JSONObject) parser.parse(new FileReader(fileName));

        JSONObject keys = (JSONObject) json.get("keys");
        int n = ((Long) keys.get("n")).intValue();
        int k = ((Long) keys.get("k")).intValue(); // k = degree + 1
        int degree = k - 1;

        // Extract first k roots (x, y)
        ArrayList<BigInteger> xs = new ArrayList<>();
        ArrayList<BigInteger> ys = new ArrayList<>();

        for (int i = 1; i <= k; i++) {
            JSONObject term = (JSONObject) json.get(String.valueOf(i));
            String baseStr = (String) term.get("base");
            String valueStr = (String) term.get("value");

            int base = Integer.parseInt(baseStr);

            BigInteger decodedX = new BigInteger(valueStr, base);
            BigInteger x = BigInteger.valueOf(i);  // x = index
            xs.add(x);
            ys.add(decodedX);
        }

        BigInteger constant = lagrangeConstant(xs, ys);

        System.out.println("Constant term c = " + constant);
    }

    private static BigInteger lagrangeConstant(ArrayList<BigInteger> xs, ArrayList<BigInteger> ys) {

        BigInteger result = BigInteger.ZERO;
        int k = xs.size();

        for (int i = 0; i < k; i++) {
            BigInteger xi = xs.get(i);
            BigInteger yi = ys.get(i);

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;

                BigInteger xj = xs.get(j);

                numerator = numerator.multiply(xj.negate());    // (0 - xj)
                denominator = denominator.multiply(xi.subtract(xj));
            }

            BigInteger term = yi.multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }
}
