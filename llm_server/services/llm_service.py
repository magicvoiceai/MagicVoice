"""
LLM Model Service
Handles interactions with language models
"""
import torch

class LLMService:
    def __init__(self, model_name=None):
        self.model_name = model_name or "gpt2"  # Default model
        self.model = None
        self.tokenizer = None
        self._load_model()

    def _load_model(self):
        """Load the LLM model"""
        try:
            from transformers import pipeline, AutoTokenizer, AutoModelForCausalLM

            # Initialize the model and tokenizer
            self.tokenizer = AutoTokenizer.from_pretrained(self.model_name)
            self.model = AutoModelForCausalLM.from_pretrained(self.model_name)

            # Set pad token if not present
            if self.tokenizer.pad_token is None:
                self.tokenizer.pad_token = self.tokenizer.eos_token

            print(f"Model {self.model_name} loaded successfully!")
        except Exception as e:
            print(f"Error loading model: {str(e)}")
            raise

    def generate_text(self, prompt, max_length=100, temperature=0.7):
        """Generate text based on the prompt"""
        try:
            inputs = self.tokenizer.encode(prompt, return_tensors="pt")

            with torch.no_grad():
                outputs = self.model.generate(
                    inputs,
                    max_length=len(inputs[0]) + max_length,
                    temperature=temperature,
                    do_sample=True,
                    pad_token_id=self.tokenizer.eos_token_id
                )

            generated_text = self.tokenizer.decode(outputs[0], skip_special_tokens=True)
            return generated_text[len(prompt):]  # Return only the generated part
        except Exception as e:
            print(f"Error generating text: {str(e)}")
            return ""

    def chat_completion(self, messages, max_length=100):
        """Generate a chat completion based on conversation history"""
        # Convert messages to a single prompt
        prompt = ""
        for msg in messages:
            role = msg.get('role', 'user')
            content = msg.get('content', '')
            prompt += f"{role.capitalize()}: {content}\n"

        prompt += "Assistant:"
        return self.generate_text(prompt, max_length=max_length)