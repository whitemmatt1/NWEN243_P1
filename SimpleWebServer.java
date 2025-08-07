import java.io.*;
import java.net.*;

public class SimpleWebServer {
    public static void main(String[] args) {
        int port = 8080;
        try {
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server running at http://localhost:" + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Connection from " + clientSocket.getInetAddress());
                handleRequest(clientSocket);
                clientSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void handleRequest(Socket clientSocket) throws IOException {
        String clientIp = getHeader(clientSocket, "X-Real-IP");

        String[] locationInfo = getLocation(clientIp);
        String city = locationInfo[0];
        String country = locationInfo[1];

        OutputStream outputStream = clientSocket.getOutputStream();
        PrintWriter out = new PrintWriter(outputStream, true);

        out.println("HTTP/1.1 200 OK");
        out.println("Content-Type: text/html");
        out.println();
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Hello! My name is Matt Whiteman!!! :)</title>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Hello! My name is Matt Whiteman!!! :)</h1>");
        out.println("<p>Your IP address is: " + clientIp + "</p>");
        out.println("<p>Your location is: " + city + ", " + country + "</p>");
        out.println("</body>");
        out.println("</html>");
        out.close();
    }

    private static String getHeader(Socket clientSocket, String headerName) throws IOException {
        InputStream inputStream = clientSocket.getInputStream();
        BufferedReader in = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        while ((line = in.readLine()) != null) {           
            if (line.startsWith(headerName + ": ")) {
            return line.substring(headerName.length() + 2);
        }
        if (line.isEmpty()) {
            break; 
        }
    }
    return null;
}

private static String[] getLocation(String ip) throws IOException {
    String urlString = "http://ip-api.com/json/" + ip;
    URL url = new URL(urlString);
    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
    connection.setRequestMethod("GET");

    BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
    StringBuilder response = new StringBuilder();
    String line;
    while ((line = in.readLine()) != null) {
        response.append(line);
    }
    in.close();

    String jsonResponse = response.toString();
    return parseLocation(jsonResponse);
}


private static String[] parseLocation(String jsonResponse) {

    String city = "Unknown";
    String country = "Unknown";

    // extracts city
    int cityStart = jsonResponse.indexOf("\"city\":\"");
    if (cityStart != -1) {
        cityStart += 8; // length of city in api
        int cityEnd = jsonResponse.indexOf("\"", cityStart);
        if (cityEnd != -1) {
            city = jsonResponse.substring(cityStart, cityEnd);
        }
    }

    // extracts country
    int countryStart = jsonResponse.indexOf("\"country\":\"");
    if (countryStart != -1) {
        countryStart += 11; // length of country in api
        int countryEnd = jsonResponse.indexOf("\"", countryStart);
        if (countryEnd != -1) {
            country = jsonResponse.substring(countryStart, countryEnd);
        }
    }

    return new String[] { city, country };
}

}