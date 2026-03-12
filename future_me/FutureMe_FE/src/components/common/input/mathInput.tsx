import { useState, ChangeEvent } from "react";

// Định nghĩa interface cho props của MathInput
interface MathInputProps {
  value: string;
  onChange: (value: string) => void;
}

const MathInput = ({ value, onChange }: MathInputProps): JSX.Element => {
  const [error, setError] = useState<string>("");

  const validateInput = (inputValue: string): boolean => {
    // Allow empty input during typing
    if (inputValue === "" || inputValue === "-") {
      setError("");
      return true;
    }

    if (inputValue.length > 6) {
      setError("Input must be 6 characters or less (including negative sign).");
      return false;
    }

    const fractionRegex = /^-?\d*\/?\d*$/; // Allow partial fraction input
    const decimalRegex = /^-?\d*\.?\d*$/; // Allow partial decimal input

    // For final validation
    const validFractionRegex = /^-?\d+\/\d+$/;
    const validDecimalRegex = /^-?\d+(\.\d{0,4})?$/;
    const validNumberRegex = /^-?\d+$/;

    // Check if it's a partial valid input
    if (fractionRegex.test(inputValue) || decimalRegex.test(inputValue)) {
      // If it's a complete input, validate it fully
      if (
        validFractionRegex.test(inputValue) ||
        validDecimalRegex.test(inputValue) ||
        validNumberRegex.test(inputValue)
      ) {
        setError("");
        return true;
      }
      // Allow partial input without error
      setError("");
      return true;
    }

    setError("Invalid format. Use decimals or fractions (e.g., -3.5 or -7/2)");
    return false;
  };

  const handleChange = (e: ChangeEvent<HTMLInputElement>): void => {
    const newValue = e.target.value;
    if (validateInput(newValue)) {
      onChange(newValue); // Gọi prop onChange để cập nhật giá trị bên ngoài
    }
  };

  return (
    <div className="p-4 max-w-sm mx-auto">
      <label className="block mb-2 font-bold">Enter your answer:</label>
      <input
        type="text"
        value={value} // Sử dụng prop value
        onChange={handleChange}
        placeholder="e.g., -3.5 or -7/2"
        className="w-full p-2 border rounded"
      />
      {error && <p className="text-red-500 mt-2">{error}</p>}
    </div>
  );
};

export default MathInput;
