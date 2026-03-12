// src/utils/consoleSecurity.ts
interface CustomConsole {
  log: (...args: any[]) => void;
  warn: (...args: any[]) => void;
  error: (...args: any[]) => void;
  info: (...args: any[]) => void;
  debug: (...args: any[]) => void;
}

class ConsoleSecurity {
  private originalConsole: Console;
  private originalFetch: typeof fetch;

  constructor() {
    this.originalConsole = { ...console }; // Sao lưu console gốc
    this.originalFetch = window.fetch.bind(window); // Sao lưu fetch gốc
  }

  // Khởi tạo bảo mật
  public initializeSecurity(): CustomConsole {
    const noop = () => {}; // Hàm rỗng

    // Tùy chỉnh console
    const guardedConsole: CustomConsole = {
      log: import.meta.env.PROD
        ? noop
        : (...args) => this.originalConsole.log(...args),
      warn: import.meta.env.PROD
        ? noop
        : (...args) => this.originalConsole.warn(...args),
      error: (...args) => this.originalConsole.error(...args), // Giữ error để debug
      info: import.meta.env.PROD
        ? noop
        : (...args) => this.originalConsole.info(...args),
      debug: import.meta.env.PROD
        ? noop
        : (...args) => this.originalConsole.debug(...args),
    };

    // Ghi đè và khóa console trong production
    if (import.meta.env.PROD) {
      Object.keys(guardedConsole).forEach((method) => {
        (console as any)[method] = (guardedConsole as any)[method];
      });

      Object.defineProperties(window, {
        console: {
          value: console,
          writable: false,
          configurable: false,
        },
      });
    }

    // Bảo vệ fetch
    this.secureFetch();

    // Kiểm tra tính toàn vẹn
    this.checkIntegrity();

    return guardedConsole;
  }

  // Bảo vệ request
  private secureFetch() {
    const secureFetch = async (url: string, options: RequestInit = {}) => {
      const secureOptions = {
        ...options,
        headers: {
          ...options.headers,
          "X-Custom-Auth": "your-secret-token", // Token bảo mật
        },
      };

      const response = await this.originalFetch(url, secureOptions);
      if (!response.headers.get("X-Server-Verify")) {
        throw new Error("Request không được xác thực từ server");
      }
      return response;
    };

    // Ghi đè fetch
    if (import.meta.env.PROD) {
      (window as any).fetch = secureFetch;

      Object.defineProperties(window, {
        fetch: {
          value: secureFetch,
          writable: false,
          configurable: false,
        },
      });
    }
  }

  // Kiểm tra tính toàn vẹn
  private checkIntegrity() {
    const originalConsole = this.originalConsole;
    const originalFetch = this.originalFetch;

    setInterval(() => {
      if (window.fetch !== originalFetch) {
        this.originalConsole.error("Phát hiện fetch bị ghi đè!");
        // Có thể thêm logic như reload: window.location.reload();
      }
      if (window.console !== originalConsole) {
        this.originalConsole.error("Phát hiện console bị thay đổi!");
      }
    }, 5000); // Kiểm tra mỗi 5 giây
  }
}

// Export instance và console tùy chỉnh
const security = new ConsoleSecurity();
export const appConsole = security.initializeSecurity();

// Export fetch bảo mật để sử dụng (nếu cần)
export const secureFetch = (url: string, options?: RequestInit) =>
  window.fetch(url, options);
