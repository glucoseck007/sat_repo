import { Outlet } from 'react-router-dom';
import HeaderComponent from '../../components/layout/header/Header';
import '../defaultLayout.scss';

const SimpleLayout: React.FC = () => {
    return (
        <div className="main-layout">
            <HeaderComponent />
            <div className="main-layout__content">
                <Outlet />
            </div>
        </div>
    );
};

export default SimpleLayout;