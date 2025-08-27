import React, { useState, useRef } from 'react';
import { View, TextInput, Button, FlatList, Text, StyleSheet, KeyboardAvoidingView, Platform, ActivityIndicator } from 'react-native';
import { askPetAssistant } from '../../api/petAssistant';

const AssistantScreen = () => {
  const [messages, setMessages] = useState([]);
  const [inputText, setInputText] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const flatListRef = useRef();

  const handleSend = async () => {
    if (inputText.trim().length === 0) {
      return;
    }

    const userMessage = { id: Date.now().toString(), text: inputText, sender: 'user' };
    setMessages(prevMessages => [...prevMessages, userMessage]);
    setInputText('');
    setIsLoading(true);

    // Desplazarse al final para ver el nuevo mensaje
    setTimeout(() => flatListRef.current.scrollToEnd({ animated: true }), 100);

    const responseText = await askPetAssistant(inputText);
    const botMessage = { id: (Date.now() + 1).toString(), text: responseText, sender: 'bot' };
    
    setMessages(prevMessages => [...prevMessages, botMessage]);
    setIsLoading(false);

    // Desplazarse al final para ver la respuesta
    setTimeout(() => flatListRef.current.scrollToEnd({ animated: true }), 100);
  };

  const renderItem = ({ item }) => (
    <View style={[styles.messageContainer, item.sender === 'user' ? styles.userMessage : styles.botMessage]}>
      <Text style={styles.messageText}>{item.text}</Text>
    </View>
  );

  return (
    <KeyboardAvoidingView 
      style={styles.container}
      behavior={Platform.OS === "ios" ? "padding" : "height"}
      keyboardVerticalOffset={90} // Ajusta este valor según sea necesario
    >
      <FlatList
        ref={flatListRef}
        data={messages}
        renderItem={renderItem}
        keyExtractor={item => item.id}
        style={styles.messageList}
        contentContainerStyle={{ paddingVertical: 10 }}
      />
      {isLoading && <ActivityIndicator style={{ margin: 10 }} size="large" color="#007BFF" />}
      <View style={styles.inputContainer}>
        <TextInput
          style={styles.input}
          value={inputText}
          onChangeText={setInputText}
          placeholder="Escribe tu consulta..."
          editable={!isLoading}
        />
        <Button title="Enviar" onPress={handleSend} disabled={isLoading} />
      </View>
    </KeyboardAvoidingView>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#f4f4f8',
  },
  messageList: {
    flex: 1,
  },
  messageContainer: {
    padding: 12,
    borderRadius: 18,
    marginVertical: 5,
    marginHorizontal: 10,
    maxWidth: '80%',
  },
  userMessage: {
    backgroundColor: '#007BFF',
    alignSelf: 'flex-end',
  },
  botMessage: {
    backgroundColor: '#e5e5ea',
    alignSelf: 'flex-start',
  },
  messageText: {
    fontSize: 16,
    color: '#000',
  },
  inputContainer: {
    flexDirection: 'row',
    padding: 10,
    borderTopWidth: 1,
    borderTopColor: '#ddd',
    backgroundColor: '#fff',
  },
  input: {
    flex: 1,
    height: 40,
    borderColor: '#ccc',
    borderWidth: 1,
    borderRadius: 20,
    paddingHorizontal: 15,
    marginRight: 10,
    backgroundColor: '#fff',
  },
});

export default AssistantScreen;