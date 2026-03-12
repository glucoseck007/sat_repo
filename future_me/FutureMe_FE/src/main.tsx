import "bootstrap/dist/css/bootstrap.min.css";
import i18n from "../i18n/i18n.ts";
import ReactDOM from "react-dom/client";
import App from "./App.tsx";
import SpinnerComponent from "./components/common/spinner/spinner.tsx";
import { I18nextProvider } from "react-i18next";
import { BrowserRouter } from "react-router-dom";
import { store } from "./redux/store.ts";
import { Provider } from "react-redux";
import 'katex/dist/katex.min.css';
import './global.scss'
// import { appConsole } from './utils/security/consoleSecurity.ts';

// appConsole.log('Khởi động ứng dụng');

ReactDOM.createRoot(document.getElementById("root")!).render(
  <I18nextProvider i18n={i18n}>
    <Provider store={store}>
      <BrowserRouter>
        <SpinnerComponent />
        <App />
      </BrowserRouter>
    </Provider>
  </I18nextProvider>
);