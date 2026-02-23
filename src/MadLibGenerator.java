import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.Iterator;
import java.util.Scanner;


public class MadLibGenerator {
    private static String d = "";
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";

    public static void main(String[] args) throws IOException {
        System.out.println("*** ChatGPT Mad Lib Generator *** ");

        d = ChatGPTInterface.generateChatGPTResponse("Write a short Mad Lib story with placeholders in [brackets]. Only include the story itself, no text before or after.");


        MyList<String> promptList = new MyLinkedList<String>();

        // Finds all the placeholders to fill in
        // Can do more efficiently with Matcher but we haven't learned that yet...
        String copyD = d;
        while(copyD.contains("[")){
            promptList.add(copyD.substring(copyD.indexOf('[') + 1, copyD.indexOf(']')));
            copyD = copyD.substring(copyD.indexOf(']')+1);
        }

        // Goes through to prints placeholders and get user input
        Scanner scanner = new Scanner(System.in);
        MyList<String> responseList = new MyLinkedList<String>();
        Iterator<String> iterator = promptList.iterator();
        while (iterator.hasNext()) {
            String placeholder = iterator.next();
            System.out.print("Enter your response for '" + placeholder + "' : ");
            System.out.flush();
            responseList.add(scanner.nextLine());
        }

        // Re-makes the new string with user inputs
        StringBuilder builder = new StringBuilder();
        Iterator<String> responses = responseList.iterator();
        String ogString = d;
        int index = 0;
        for(int i = 0; i < promptList.size(); i++){
            int open = ogString.indexOf('[', index);
            int close = ogString.indexOf(']', open);

            if (open == -1 || close == -1) break;

            builder.append(ogString, index, open);

            builder.append(GREEN).append(responses.next()).append(RESET);
            index = close + 1;
        }
        builder.append(ogString.substring(index));
        System.out.println(builder);
    }
}


class ChatGPTInterface {
    public static String generateChatGPTResponse(String prompt)
            throws IOException {
        String urlString = "https://us.api.openai.com/v1/chat/completions",
                //apiKey = prompt;
                apiKey = "", // Enter your API Key here.
                model = "gpt-4.1";
        try {
            URL url = URI.create(urlString).toURL();
            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Authorization", "Bearer " + apiKey);
            connection.setRequestProperty("Content-Type", "application/json");
// The request body
            String body = "{\"model\": \"" + model +
                    "\", \"messages\": [{\"role\": \"user\", \"content\": \"" +
                    prompt + "\"}]}";
            connection.setDoOutput(true);
            OutputStreamWriter writer =
                    new OutputStreamWriter(connection.getOutputStream());
            writer.write(body);
            writer.flush();
            writer.close();
// Response from ChatGPT
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();
// Extract the message from the JSON response.
            return extractMessageFromJSONResponse(response.toString());
        } catch (IOException e) {
            throw new IOException("Cannot connect to ChatGPT at " +
                    urlString + ".");
        }
    }

    private static String extractMessageFromJSONResponse(String response) {
        int start = response.indexOf("content") + 11;
        return response.substring(start, response.indexOf("\"", start));
        }
}