import { Outlet } from 'react-router-dom';
import HeaderComponent from '../../components/layout/header/Header';
import FooterComponent from '../../components/layout/footer/Footer';
import '../defaultLayout.scss';

const DefaultLayout: React.FC = () => {
    return (
        <div className="main-layout">
            <HeaderComponent />
            <div className="main-layout__content">
                <Outlet />
            </div>
            <FooterComponent />
        </div>
    );
};

export default DefaultLayout;