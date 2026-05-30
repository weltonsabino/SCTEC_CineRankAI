import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Navbar from './components/Navbar/Navbar';
import HomePage from './pages/Home/HomePage';
import MoviesPage from './pages/Movies/MoviesPage';
import MovieFormPage from './pages/Movies/MovieFormPage';
import RankingPage from './pages/Ranking/RankingPage';
import StatisticsPage from './pages/Statistics/StatisticsPage';

/**
 * Componente raiz da aplicação. Define as rotas da SPA.
 */
function App() {
  return (
    <BrowserRouter>
      <Navbar />
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/movies" element={<MoviesPage />} />
        <Route path="/movies/new" element={<MovieFormPage />} />
        <Route path="/ranking" element={<RankingPage />} />
        <Route path="/statistics" element={<StatisticsPage />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
